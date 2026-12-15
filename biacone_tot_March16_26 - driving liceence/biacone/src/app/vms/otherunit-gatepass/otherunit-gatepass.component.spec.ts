import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OtherunitGatepassComponent } from './otherunit-gatepass.component';

describe('OtherunitGatepassComponent', () => {
  let component: OtherunitGatepassComponent;
  let fixture: ComponentFixture<OtherunitGatepassComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OtherunitGatepassComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherunitGatepassComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
