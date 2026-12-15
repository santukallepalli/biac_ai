import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersInteriorComponent } from './masters-interior.component';

describe('MastersInteriorComponent', () => {
  let component: MastersInteriorComponent;
  let fixture: ComponentFixture<MastersInteriorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersInteriorComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersInteriorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
