import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassapprovallistComponent } from './passapprovallist.component';

describe('PassapprovallistComponent', () => {
  let component: PassapprovallistComponent;
  let fixture: ComponentFixture<PassapprovallistComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassapprovallistComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassapprovallistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
