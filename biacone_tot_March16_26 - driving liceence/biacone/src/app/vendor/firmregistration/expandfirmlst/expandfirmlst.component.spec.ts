import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ExpandfirmlstComponent } from './expandfirmlst.component';

describe('ExpandfirmlstComponent', () => {
  let component: ExpandfirmlstComponent;
  let fixture: ComponentFixture<ExpandfirmlstComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ ExpandfirmlstComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExpandfirmlstComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
